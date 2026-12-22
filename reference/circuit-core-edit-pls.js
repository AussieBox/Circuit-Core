export function fpModelFormat() {
    const dialog = new Dialog({
        title: "Create First Person Animator",
        id: "first_person_animations",
        form: {
            item_model_file: {
                label: "Item Model File",
                type: "file",
                extensions: ["json"],
                readtype: "text",
                filetype: "Circuit Core Item",
                return_as: "file"
            },
        },
        onConfirm() {
            const result = this.getFormResult();
            const file = result ? result.item_model_file : null;

            if (!file || !file.content) {
                Blockbench.showMessageBox({
                    title: "Error",
                    message: "No file was selected!"
                });
                return;
            }

            try {
                const data = JSON.parse(file.content);

                if (data.format !== "circuit_core_item") {
                    Blockbench.showMessageBox({
                        title: "Import Error",
                        message: "This file is not a Circuit Core item export. Expected format \"circuit_core_item\"."
                    });
                    return;
                }

                if (data.has_special_model || !data.faces || data.faces.length === 0) {
                    Blockbench.showMessageBox({
                        title: "Unsupported Item",
                        message: "This item uses a special model and has no exportable geometry."
                    });
                    return;
                }

                const display = data.display && data.display.firstperson_righthand;
                if (!display) {
                    Blockbench.showMessageBox({
                        title: "Import Error",
                        message: "The export is missing the first-person right-hand display transform."
                    });
                    return;
                }

                const missingTexture = data.textures.find(t => !t.source);
                if (missingTexture) {
                    Blockbench.showMessageBox({
                        title: "Import Error",
                        message: `The export has no image data for texture "${missingTexture.name}".`
                    });
                    return;
                }

                Project.select();

                const tex = data.textures.map(t => new Texture({ name: t.name }).fromDataURL(t.source).add(false));

                data.textures.forEach((t, i) => {
                    if (t.height > t.width && t.mcmeta) {
                        try {
                            const mcmeta = JSON.parse(t.mcmeta);
                            const frametime = mcmeta.animation && mcmeta.animation.frametime;
                            if (typeof frametime === "number" && frametime > 0) {
                                tex[i].frame_time = frametime;
                            }
                        } catch (error) {
                            console.warn(`Invalid mcmeta for texture ${t.name}`, error);
                        }
                    }
                });

                // Right hand in the Blockbench preview: the editor locks its camera to
                // (0, 24, 32.4) looking down -Z, and vanilla places the right hand at
                // (0.56, -0.52, -0.72) blocks from the camera, i.e. (8.96, 15.68, 20.88) here.
                const HAND = [8.96, 15.68, 20.88];
                const origin = HAND.V3_add(display.applied_translation);
                const group = new Group({
                    name: "Item",
                    origin,
                    rotation: display.blockbench_rotation
                }).init();

                // Bone groups cannot scale in Blockbench, so bake the display scale into the
                // vertices relative to the shared origin.
                const scale = display.scale;
                for (const f of data.faces) {
                    const mesh = new Mesh({
                        name: "face",
                        origin,
                        vertices: {}
                    }).addTo(group).init();
                    const keys = mesh.addVertices(...f.vertices.map(v => [
                        (v[0] - 8) * scale[0],
                        (v[1] - 8) * scale[1],
                        (v[2] - 8) * scale[2]
                    ]));
                    const uv = {};
                    keys.forEach((k, i) => uv[k] = f.uv[i]);
                    mesh.addFaces(new MeshFace(mesh, {
                        vertices: keys,
                        uv,
                        texture: tex[f.texture].uuid
                    }));
                }

                Canvas.updateAll();

                const armGroup = new Group({
                    name: "Arm",
                    origin: new THREE.Vector3(0, 0, 0)
                }).init();
                const armWrapper = new Group({
                    name: "Arm (EDIT CHILD GROUP)",
                    origin: new THREE.Vector3(0, 0, 0)
                }).init();

                const arm = new Cube({
                    name: "ArmCube",
                    from: [-2, 0, -2],
                    to: [2, 12, 2]
                }).init();

                arm.addTo(armGroup);
                armGroup.addTo(armWrapper);

                const armOffset = [
                    8,
                    10,
                    22
                ];

                shiftGeometryOnly(armWrapper, armOffset);

                Canvas.updateAll();

                let armCenter = getCenter(armGroup);
                if (armCenter) {
                    armGroup.origin = armCenter;
                    armWrapper.origin = armCenter;
                }

                armWrapper.rotation = [-95.42, -40.58, 64.01];

                Canvas.updateAll();

                const otherArmGroup = new Group({
                    name: "Other Arm",
                    origin: new THREE.Vector3(0, 0, 0)
                }).init();
                const otherArmWrapper = new Group({
                    name: "Other Arm (EDIT CHILD GROUP)",
                    origin: new THREE.Vector3(0, 0, 0)
                }).init();

                const otherArm = new Cube({
                    name: "OtherArmCube",
                    from: [-2, 0, -2],
                    to: [2, 12, 2]
                }).init();

                otherArm.addTo(otherArmGroup);
                otherArmGroup.addTo(otherArmWrapper);

                const otherArmOffset = [
                    -8,
                    10,
                    22
                ];

                shiftGeometryOnly(otherArmWrapper, otherArmOffset);

                Canvas.updateAll();

                let otherArmCenter = getCenter(otherArmGroup);
                if (otherArmCenter) {
                    otherArmGroup.origin = otherArmCenter;
                    otherArmWrapper.origin = otherArmCenter;
                }

                otherArmWrapper.rotation = [-95.42, 40.58, -64.01];

                Canvas.updateAll();

                Blockbench.showStatusMessage(`Loaded item model: ${file.name}`, 3000);
            } catch (error) {
                console.error(error);
                Blockbench.showMessageBox({
                    title: "Import Error",
                    message: "Failed to import item model."
                });
            }
        }
    });

    return new ModelFormat("first_person_animations", {
        id: "first_person_animations",
        icon: "view_in_ar",
        name: "First Person Animations",
        description: "Create first-person animations for Circuit Core.",
        category: "minecraft",
        target: "Minecraft: Java Edition",
        box_uv: false,
        optional_box_uv: true,
        single_texture: false,
        animated_textures: true,
        bone_rig: true,
        centered_grid: true,
        rotate_cubes: true,
        uv_rotation: true,
        select_texture_for_particles: true,
        animation_files: true,
        display_mode: true,
        edit_mode: false,
        paint_mode: false,
        animation_mode: true,
        rotation_limit: false,
        rotation_snap: false,
        meshes: true,
        codec: Codecs.project,
        animation_codec: Codecs.bedrock.format.animation_codec,
        onSetup(project, newModel) {
            if (newModel) dialog.show();
        }
    });
}

function getCenter(group) {
    let max = [-Infinity, -Infinity, -Infinity];
    let min = [ Infinity,  Infinity,  Infinity];

    if (!(group instanceof Group)) return [0, 0, 0];

    group.forEachChild(element => {
        if (!(element instanceof Group && !Format.bone_rig) && element.getWorldCenter) {
            const pos = element.getWorldCenter();
            min[0] = Math.min(pos.x, min[0]);	max[0] = Math.max(pos.x, max[0]);
            min[1] = Math.min(pos.y, min[1]);	max[1] = Math.max(pos.y, max[1]);
            min[2] = Math.min(pos.z, min[2]);	max[2] = Math.max(pos.z, max[2]);
        }
    })

    let center = (min[0] === Infinity) ? [0, 0, 0] : max.V3_add(min).V3_divide(2, 2, 2);

    if (!Format.centered_grid) {
        center = center.V3_add([8, 0, 8]);
    }

    return center;
}

function shiftGeometryOnly(targetGroup, offset) {
    let rawElements = [];

    function gather(grp) {
        if (!grp || !grp.children) return;
        grp.children.forEach(child => {
            if (child.children) gather(child);
            else rawElements.push(child);
        });
    }
    gather(targetGroup);

    rawElements.forEach(element => {
        if (element.from && element.to) {
            element.from = [element.from[0] + offset[0], element.from[1] + offset[1], element.from[2] + offset[2]];
            element.to   = [element.to[0]   + offset[0], element.to[1]   + offset[1], element.to[2]   + offset[2]];
        }
        if (element.vertices) {
            for (let id in element.vertices) {
                let v = element.vertices[id];
                v.x += offset[0];
                v.y += offset[1];
                v.z += offset[2];
            }
        }
        if (element.origin) {
            element.origin = [element.origin[0] + offset[0], element.origin[1] + offset[1], element.origin[2] + offset[2]];
        }
    });
}
