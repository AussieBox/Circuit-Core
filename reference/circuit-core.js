(() => {
  // src/modelformat/fp_modelformat.js
  function fpModelFormat() {
    const dialog = new Dialog({
      title: "Create First Person Animator",
      id: "first_person_animations",
      form: {
        item_model_file: {
          label: "Item Model File",
          type: "file",
          extensions: ["bbmodel"],
          readtype: "text",
          filetype: "Blockbench Model",
          return_as: "file"
        }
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
          const modelData = JSON.parse(file.content);
          Project.select();
          Codecs.project.merge(modelData, file.path);
          const group = new Group({
            name: "Item",
            origin: new THREE.Vector3(0, 0, 0)
          }).init();
          let rootGroups = Group.all.filter((g) => !g.parent || g.parent === "root");
          rootGroups.forEach((pgroup) => {
            if (pgroup !== group) {
              pgroup.addTo(group);
            }
          });
          let rootElements = Outliner.elements.filter((element) => {
            return !(element instanceof Group) && (!element.parent || element.parent === "root");
          });
          rootElements.forEach((element) => {
            element.addTo(group);
          });
          Canvas.updateAll();
          const positionalOffset = [
            3.35 + 1.13 + 10,
            6.2 + 3.2 - 4.5,
            11 + 1.13 - 12.5
          ];
          shiftGeometryOnly(group, positionalOffset);
          Canvas.updateAll();
          let newCenter = getCenter(group);
          if (newCenter) group.origin = newCenter;
          group.mesh.rotation.order = "YZX";
          group.rotation = [0, -90, 25];
          group.scale = [0.68, 0.68, 0.68];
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
          Blockbench.showStatusMessage(`Loaded item model: ${file.name}`, 3e3);
        } catch (error) {
          console.error(error);
          Blockbench.showMessageBox({
            title: "Import Error",
            message: "Failed to import Blockbench file."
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
    let min = [Infinity, Infinity, Infinity];
    if (!(group instanceof Group)) return [0, 0, 0];
    group.forEachChild((element) => {
      if (!(element instanceof Group && !Format.bone_rig) && element.getWorldCenter) {
        const pos = element.getWorldCenter();
        min[0] = Math.min(pos.x, min[0]);
        max[0] = Math.max(pos.x, max[0]);
        min[1] = Math.min(pos.y, min[1]);
        max[1] = Math.max(pos.y, max[1]);
        min[2] = Math.min(pos.z, min[2]);
        max[2] = Math.max(pos.z, max[2]);
      }
    });
    let center = min[0] === Infinity ? [0, 0, 0] : max.V3_add(min).V3_divide(2, 2, 2);
    let isMesh = typeof TextureMesh !== "undefined" && TextureMesh.all && TextureMesh.all.length > 0;
    if (isMesh && group.name === "Item") {
      center[0] += 8;
      center[1] -= 8;
      center[2] += 0.5;
    }
    if (!Format.centered_grid) {
      center = center.V3_add([8, 0, 8]);
    }
    return center;
  }
  function shiftGeometryOnly(targetGroup, offset) {
    let rawElements = [];
    function gather(grp) {
      if (!grp || !grp.children) return;
      grp.children.forEach((child) => {
        if (child.children) gather(child);
        else rawElements.push(child);
      });
    }
    gather(targetGroup);
    rawElements.forEach((element) => {
      if (element.from && element.to) {
        element.from = [element.from[0] + offset[0], element.from[1] + offset[1], element.from[2] + offset[2]];
        element.to = [element.to[0] + offset[0], element.to[1] + offset[1], element.to[2] + offset[2]];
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

  // src/circuit-core.js
  var FP_MODELFORMAT;
  var renderFrameEvent;
  Plugin.register("circuit-core", {
    title: "Circuit Core Utils",
    author: "AussieBox",
    icon: "icon",
    description: "Provides utilities for Circuit Core, including a first person animation editor.",
    version: "1.0.0",
    variant: "desktop",
    await_loading: true,
    "tags": [
      "Minecraft: Java Edition"
    ],
    onload() {
      FP_MODELFORMAT = fpModelFormat();
      DisplayMode.load(0);
      renderFrameEvent = Blockbench.on("render_frame", (data) => {
        if (Project && Project.format.id === "first_person_animations") {
          if (Project.mode === "animate") {
            if (main_preview && DisplayMode) {
              DisplayMode.loadFirstRight();
              main_preview.controls.enablePan = false;
              main_preview.controls.enableZoom = false;
              main_preview.controls.enableRotate = false;
              main_preview.controls.target.set(0, 24, 0);
              main_preview.camera.position.set(0, 24, 32.4);
              main_preview.camera.up.set(0, 1, 0);
              main_preview.camera.setFocalLength(getOptimalFocalLength());
              main_preview.controls.update();
            }
          } else {
            Modes.options["display"].trigger();
            Project.format.display_mode = false;
            Modes.options["animate"].trigger();
          }
        } else {
          if (main_preview) {
            main_preview.controls.enablePan = true;
            main_preview.controls.enableZoom = true;
            main_preview.controls.enableRotate = true;
            main_preview.controls.update();
          }
        }
      });
    },
    onunload() {
      if (FP_MODELFORMAT) FP_MODELFORMAT.delete();
      if (renderFrameEvent) renderFrameEvent.delete();
    }
  });
  function getOptimalFocalLength() {
    if (main_preview.camera.aspect > 1.7) {
      return 18 / main_preview.camera.aspect;
    } else if (main_preview.camera.aspect > 1) {
      return 16.57 + -3.57 * main_preview.camera.aspect;
    } else {
      return 13 * main_preview.camera.aspect;
    }
  }
})();
